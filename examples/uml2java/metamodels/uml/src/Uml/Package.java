/**
 */
package Uml;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Package</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Uml.Package#getNestedPackages <em>Nested Packages</em>}</li>
 *   <li>{@link Uml.Package#getNestingPackage <em>Nesting Package</em>}</li>
 *   <li>{@link Uml.Package#getPackagedElements <em>Packaged Elements</em>}</li>
 * </ul>
 *
 * @see Uml.UmlPackage#getPackage()
 * @model
 * @generated
 */
public interface Package extends NamedElement {
	/**
	 * Returns the value of the '<em><b>Nested Packages</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.Package}.
	 * It is bidirectional and its opposite is '{@link Uml.Package#getNestingPackage <em>Nesting Package</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Nested Packages</em>' containment reference list.
	 * @see Uml.UmlPackage#getPackage_NestedPackages()
	 * @see Uml.Package#getNestingPackage
	 * @model opposite="nestingPackage" containment="true"
	 * @generated
	 */
	EList<Package> getNestedPackages();

	/**
	 * Returns the value of the '<em><b>Nesting Package</b></em>' container reference.
	 * It is bidirectional and its opposite is '{@link Uml.Package#getNestedPackages <em>Nested Packages</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Nesting Package</em>' container reference.
	 * @see #setNestingPackage(Package)
	 * @see Uml.UmlPackage#getPackage_NestingPackage()
	 * @see Uml.Package#getNestedPackages
	 * @model opposite="nestedPackages" transient="false"
	 * @generated
	 */
	Package getNestingPackage();

	/**
	 * Sets the value of the '{@link Uml.Package#getNestingPackage <em>Nesting Package</em>}' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Nesting Package</em>' container reference.
	 * @see #getNestingPackage()
	 * @generated
	 */
	void setNestingPackage(Package value);

	/**
	 * Returns the value of the '<em><b>Packaged Elements</b></em>' containment reference list.
	 * The list contents are of type {@link Uml.PackageableElement}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Packaged Elements</em>' containment reference list.
	 * @see Uml.UmlPackage#getPackage_PackagedElements()
	 * @model containment="true"
	 * @generated
	 */
	EList<PackageableElement> getPackagedElements();

} // Package
