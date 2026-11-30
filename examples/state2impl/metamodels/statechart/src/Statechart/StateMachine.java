/**
 */
package Statechart;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>State Machine</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Statechart.StateMachine#getRegions <em>Regions</em>}</li>
 * </ul>
 *
 * @see Statechart.StatechartPackage#getStateMachine()
 * @model
 * @generated
 */
public interface StateMachine extends NamedElement {
	/**
	 * Returns the value of the '<em><b>Regions</b></em>' containment reference list.
	 * The list contents are of type {@link Statechart.Region}.
	 * It is bidirectional and its opposite is '{@link Statechart.Region#getStatechart <em>Statechart</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Regions</em>' containment reference list.
	 * @see Statechart.StatechartPackage#getStateMachine_Regions()
	 * @see Statechart.Region#getStatechart
	 * @model opposite="statechart" containment="true"
	 * @generated
	 */
	EList<Region> getRegions();

} // StateMachine
