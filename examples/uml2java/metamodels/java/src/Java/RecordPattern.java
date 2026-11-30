/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Record Pattern</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.RecordPattern#getType <em>Type</em>}</li>
 *   <li>{@link Java.RecordPattern#getPatterns <em>Patterns</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getRecordPattern()
 * @model
 * @generated
 */
public interface RecordPattern extends Pattern {
	/**
	 * Returns the value of the '<em><b>Type</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Type</em>' containment reference.
	 * @see #setType(ClassOrInterfaceType)
	 * @see Java.JavaPackage#getRecordPattern_Type()
	 * @model containment="true" required="true"
	 * @generated
	 */
	ClassOrInterfaceType getType();

	/**
	 * Sets the value of the '{@link Java.RecordPattern#getType <em>Type</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Type</em>' containment reference.
	 * @see #getType()
	 * @generated
	 */
	void setType(ClassOrInterfaceType value);

	/**
	 * Returns the value of the '<em><b>Patterns</b></em>' containment reference list.
	 * The list contents are of type {@link Java.Pattern}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Patterns</em>' containment reference list.
	 * @see Java.JavaPackage#getRecordPattern_Patterns()
	 * @model containment="true"
	 * @generated
	 */
	EList<Pattern> getPatterns();

} // RecordPattern
